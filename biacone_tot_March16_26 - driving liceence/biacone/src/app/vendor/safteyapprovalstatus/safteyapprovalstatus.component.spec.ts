import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { SafteyapprovalstatusComponent } from './safteyapprovalstatus.component';

describe('SafteyapprovalstatusComponent', () => {
  let component: SafteyapprovalstatusComponent;
  let fixture: ComponentFixture<SafteyapprovalstatusComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ SafteyapprovalstatusComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SafteyapprovalstatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
