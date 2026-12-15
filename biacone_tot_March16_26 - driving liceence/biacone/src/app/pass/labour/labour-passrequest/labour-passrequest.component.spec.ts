import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { LabourPassrequestComponent } from './labour-passrequest.component';

describe('LabourPassrequestComponent', () => {
  let component: LabourPassrequestComponent;
  let fixture: ComponentFixture<LabourPassrequestComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ LabourPassrequestComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LabourPassrequestComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
