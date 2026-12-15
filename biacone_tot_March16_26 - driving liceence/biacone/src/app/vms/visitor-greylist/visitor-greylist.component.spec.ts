import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VisitorGreylistComponent } from './visitor-greylist.component';

describe('VisitorGreylistComponent', () => {
  let component: VisitorGreylistComponent;
  let fixture: ComponentFixture<VisitorGreylistComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VisitorGreylistComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VisitorGreylistComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
