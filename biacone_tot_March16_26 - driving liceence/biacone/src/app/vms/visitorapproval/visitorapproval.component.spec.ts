import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VisitorapprovalComponent } from './visitorapproval.component';

describe('VisitorapprovalComponent', () => {
  let component: VisitorapprovalComponent;
  let fixture: ComponentFixture<VisitorapprovalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VisitorapprovalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VisitorapprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
